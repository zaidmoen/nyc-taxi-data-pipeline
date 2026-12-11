"""Download an official public yellow taxi monthly file for local experiments."""
import argparse
import datetime
import pathlib
import shutil
import tempfile
import urllib.request


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("month", help="YYYY-MM, e.g. 2025-01")
    parser.add_argument("--directory", default="data/raw")
    args = parser.parse_args()
    try:
        month = datetime.date.fromisoformat(args.month + "-01")
        if month.strftime("%Y-%m") != args.month:
            raise ValueError()
    except ValueError:
        parser.error("month must have format YYYY-MM")
    directory = pathlib.Path(args.directory)
    directory.mkdir(parents=True, exist_ok=True)
    name = f"yellow_tripdata_{args.month}.parquet"
    dest = directory / name
    if dest.exists():
        raise SystemExit(f"Already exists: {dest}. Remove explicitly to download again.")
    url = f"https://d37ci6vzurychx.cloudfront.net/trip-data/{name}"
    temporary = None
    try:
        with tempfile.NamedTemporaryFile(dir=directory, delete=False) as out:
            temporary = pathlib.Path(out.name)
            with urllib.request.urlopen(url, timeout=60) as response:
                shutil.copyfileobj(response, out)
        with temporary.open("rb") as f:
            if f.read(4) != b"PAR1":
                raise ValueError("Missing Parquet header")
            f.seek(-4, 2)
            if f.read(4) != b"PAR1":
                raise ValueError("Missing Parquet footer")
        temporary.replace(dest)
        print(f"Downloaded {dest} ({dest.stat().st_size:,} bytes)")
    finally:
        if temporary is not None:
            temporary.unlink(missing_ok=True)


if __name__ == "__main__":
    main()
